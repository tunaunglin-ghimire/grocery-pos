import { useRouter } from "expo-router";
import { Text, View } from "react-native";

export default function Home() {
  const router = useRouter();
  return (
    <View className="flex-1 items-center  bg-slate-100 p-6 mt-20">
      <View className="mb-6 w-full rounded-2xl bg-blue-200 p-6 shadow-sm display: flex flex-row items-center justify-between shadow-slate-600 ">
        <Text className="text-2xl font-extrabold text-slate-900">
          Arzuro POS
        </Text>
        <Text className=" text-slate-700">
          {new Date().toLocaleString("en-GB", {
            day: "2-digit",
            month: "short",
            year: "numeric",
          })}
        </Text>
      </View>
    </View>
  );
}
